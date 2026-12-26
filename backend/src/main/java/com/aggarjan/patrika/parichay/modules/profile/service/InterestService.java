package com.aggarjan.patrika.parichay.modules.profile.service;

import com.aggarjan.patrika.parichay.core.exception.BadRequestException;
import com.aggarjan.patrika.parichay.core.exception.ResourceNotFoundException;
import com.aggarjan.patrika.parichay.modules.auth.service.EmailService;
import com.aggarjan.patrika.parichay.modules.profile.model.BioData;
import com.aggarjan.patrika.parichay.modules.profile.model.Interest;
import com.aggarjan.patrika.parichay.modules.profile.repository.BioDataRepo;
import com.aggarjan.patrika.parichay.modules.profile.repository.InterestRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.function.Function;

@Service
@RequiredArgsConstructor
public class InterestService {

    public record Item(Long id, Interest.Status status, BioData profile, LocalDateTime createdAt) {
    }

    public record Inbox(List<Item> received, List<Item> sent) {
    }

    private final InterestRepo interests;
    private final BioDataRepo bioDataRepo;
    private final ProfileService profileService;
    private final EmailService emailService;

    @Value("${app.frontend.base-url}")
    private String frontendBaseUrl;

    @Transactional
    public void send(Long receiverId, String email) {
        BioData sender = bioDataRepo.findByUser_Email(email)
                .filter(InterestService::isActive)
                .orElseThrow(() -> new BadRequestException("Activate your membership to send interest"));
        BioData receiver = bioDataRepo.findById(receiverId)
                .filter(InterestService::isActive)
                .orElseThrow(() -> new ResourceNotFoundException("Profile not found"));
        if (sender.getId().equals(receiver.getId())) {
            throw new BadRequestException("You cannot send interest to yourself");
        }

        // They had already sent one, so both sides are now interested.
        var theirs = interests.findBySender_IdAndReceiver_Id(receiver.getId(), sender.getId());
        if (theirs.isPresent()) {
            accept(theirs.get());
            return;
        }
        if (interests.findBySender_IdAndReceiver_Id(sender.getId(), receiver.getId()).isPresent()) {
            return;
        }
        interests.save(new Interest(sender, receiver));
        notify(receiver, "Someone is interested in your profile",
                sender.getFullName() + " has sent you an interest on Parichay.");
    }

    @Transactional
    public void respond(Long interestId, Interest.Status answer, String email) {
        // Someone else's interest is reported as missing, so ids cannot be probed.
        Interest interest = interests.findById(interestId)
                .filter(i -> bioDataRepo.findByUser_Email(email)
                        .map(own -> own.getId().equals(i.getReceiver().getId()))
                        .orElse(false))
                .orElseThrow(() -> new ResourceNotFoundException("Interest not found"));
        if (answer == Interest.Status.PENDING || interest.getStatus() != Interest.Status.PENDING) {
            throw new BadRequestException("This interest has already been answered");
        }
        if (answer == Interest.Status.ACCEPTED) {
            accept(interest);
        } else {
            interest.setStatus(answer);
            interests.save(interest);
        }
    }

    @Transactional(readOnly = true)
    public Inbox inbox(String email) {
        var own = bioDataRepo.findByUser_Email(email);
        if (own.isEmpty()) {
            return new Inbox(List.of(), List.of());
        }
        Long id = own.get().getId();
        return new Inbox(
                items(interests.findAllByReceiver_IdOrderByIdDesc(id), Interest::getSender, email),
                items(interests.findAllBySender_IdOrderByIdDesc(id), Interest::getReceiver, email));
    }

    private List<Item> items(List<Interest> list, Function<Interest, BioData> other, String email) {
        return list.stream()
                .filter(i -> isActive(other.apply(i)))
                .map(i -> new Item(i.getId(), i.getStatus(), profileService.viewAs(other.apply(i), email),
                        i.getCreatedAt()))
                .toList();
    }

    private void accept(Interest interest) {
        if (interest.getStatus() == Interest.Status.ACCEPTED) {
            return;
        }
        interest.setStatus(Interest.Status.ACCEPTED);
        interests.save(interest);
        notify(interest.getSender(), "Your interest was accepted",
                interest.getReceiver().getFullName() + " has accepted your interest on Parichay.");
    }

    private void notify(BioData to, String subject, String message) {
        emailService.send(to.getUser().getEmail(), subject,
                message + "\n\nSee it here: " + frontendBaseUrl + "/dashboard/interests");
    }

    private static boolean isActive(BioData bioData) {
        return "ACTIVE".equals(bioData.getMembershipStatus().getName());
    }
}

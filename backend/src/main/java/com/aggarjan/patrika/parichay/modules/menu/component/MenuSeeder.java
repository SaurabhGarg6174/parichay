package com.aggarjan.patrika.parichay.modules.menu.component;

import com.aggarjan.patrika.parichay.modules.menu.model.Menu;
import com.aggarjan.patrika.parichay.modules.menu.repository.MenuRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
public class MenuSeeder implements CommandLineRunner {

    private final MenuRepository menuRepository;

    @Override
    public void run(String... args) {
        List<Menu> wanted = List.of(
                menu("Home", "/dashboard", "Home", 1, "USER", "ADMIN"),
                menu("Matches", "/dashboard/matches", "Heart", 2, "USER"),
                menu("Interests", "/dashboard/interests", "Send", 3, "USER"),
                menu("My Bio-Data", "/dashboard/profile", "User", 4, "USER"),
                menu("Membership", "/dashboard/payment/memberships", "CreditCard", 5, "USER"),
                menu("Review Profiles", "/dashboard/admin/profiles", "ShieldCheck", 6, "ADMIN"),
                menu("Users", "/dashboard/admin/users", "Users", 7, "ADMIN"),
                menu("Business Directory", "/dashboard/business-directory", "Store", 8, "USER", "ADMIN"),
                menu("Reports", "/dashboard/admin/reports", "Flag", 9, "ADMIN"));

        // Menus live in the database, so rewrite them whenever this list changes.
        if (!signature(menuRepository.findAllByOrderByOrderIndexAsc()).equals(signature(wanted))) {
            menuRepository.deleteAll();
            menuRepository.saveAll(wanted);
        }
    }

    private static Menu menu(String title, String path, String icon, int order, String... roles) {
        return Menu.builder().title(title).path(path).icon(icon).orderIndex(order)
                .roles(new ArrayList<>(List.of(roles))).build();
    }

    private static List<String> signature(List<Menu> menus) {
        return menus.stream().map(m -> m.getTitle() + "|" + m.getPath() + "|" + m.getIcon()).toList();
    }
}

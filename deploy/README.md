# Deploy on an Oracle Cloud Always Free VM

One VM runs the database, backend, frontend and HTTPS proxy (Caddy).

## 1. Create the VM

- Sign up at https://www.oracle.com/cloud/free/ (needs a card). Pick a home region near your users, such as Mumbai or Hyderabad. It cannot be changed later.
- Compute, Instances, Create instance.
  - Image: Ubuntu 24.04
  - Shape: Ampere `VM.Standard.A1.Flex`, 2 OCPU, 12 GB
  - Download the SSH private key when offered.
- Note the public IP address.
- Networking, your VCN, Security List: add ingress rules for TCP 80 and 443 from `0.0.0.0/0`.

## 2. Choose a hostname

Use your own domain (add an A record pointing to the public IP), or for testing
use `<IP-with-dashes>.sslip.io`, for example `203-0-113-10.sslip.io`.

## 3. Prepare the server

```bash
ssh -i /path/to/key ubuntu@<PUBLIC_IP>

# Ubuntu images on Oracle also block ports in iptables
sudo iptables -I INPUT -p tcp -m multiport --dports 80,443 -j ACCEPT
sudo netfilter-persistent save

curl -fsSL https://get.docker.com | sudo sh
sudo usermod -aG docker ubuntu
exit   # log in again so the group applies
```

## 4. Start the app

```bash
git clone https://github.com/SaurabhGarg6174/parichay.git
cd parichay/deploy
cp env.example .env
chmod 600 .env
nano .env        # fill in every value
docker compose up -d --build
docker compose logs -f backend   # wait for "Started ParichayApplication"
```

Open `https://<DOMAIN>`.

## 5. Move data from Aiven (optional)

Run on the server, before anyone registers on the new site. The URI is the
"Service URI" shown in the Aiven console.

```bash
read -rs AIVEN_URI    # paste the URI, press Enter
docker compose stop backend
docker compose exec -T db pg_dump "$AIVEN_URI" --no-owner --no-acl --clean --if-exists \
  | docker compose exec -T db psql -U parichay -d parichay_db
docker compose start backend
unset AIVEN_URI
```

Uploaded photos cannot be moved (Render has already deleted them). Upload again.

## 6. Make a user an admin

Register on the site first, then:

```bash
docker compose exec db psql -U parichay -d parichay_db -c \
"INSERT INTO users_roles (user_id, role_id)
 SELECT u.id, r.id FROM users u, roles r
 WHERE u.email = 'you@example.com' AND r.name = 'ADMIN'
 ON CONFLICT DO NOTHING;"
```

## Everyday commands

```bash
# Update to the latest code
git pull && docker compose up -d --build

# Back up database and photos (copy the files off the server)
docker compose exec -T db pg_dump -U parichay parichay_db | gzip > db-$(date +%F).sql.gz
docker compose cp backend:/app/uploads ./uploads-$(date +%F)
```

`docker compose down` keeps your data. `docker compose down -v` deletes it.

## Before real members

Payment, photo-request and upload checks in the backend still need fixing.

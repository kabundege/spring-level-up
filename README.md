# The Ultimate Spring Boot Course

This repository contains the starter project for Part 2 of my Spring Boot course:

[https://codewithmosh.com/p/spring-boot-building-apis](https://codewithmosh.com/p/spring-boot-building-apis)

## About this Repository 

This project is based on the final project from Part 1 of the course, but I’ve cleaned it up and removed unnecessary playground code so we can focus on building APIs in Part 2.

You’ll be cloning this repository and coding along with me as we extend the project.

To get started, clone the repository to your local machine:

```sh
git clone https://github.com/mosh-hamedani/spring-api-starter

cd spring-api
```

## Automatic EC2 deployment

A push to `main` runs CI in `.github/workflows/ci.yml`. After tests and image publishing succeed, `.github/workflows/deploy.yml` deploys the image tagged with that commit SHA. It copies `compose.yaml` to EC2 and runs Compose pull and up with the server's `.env` and `.image` files. Pull requests build without deploying.

### Deploying and rolling back

Check the CI and Deploy to EC2 runs in the Actions tab after a push. The deployment waits for the application container to accept TCP connections on port 8080 and for the database container to become healthy. The application check confirms connectivity only. For a rollback, open **Actions → Deploy to EC2 → Run workflow** and enter the full commit SHA of a previously published image. The workflow uses the Compose file from that commit as well. Database migrations are not reversed by an image rollback, so check compatibility before rolling back.

For a manual Compose deployment, set `IMAGE` to the full published image reference and use `docker compose --env-file .env up -d --wait --no-build`. The production Compose file requires an image reference.

### One-time EC2 setup

1. Install Docker Engine, the Docker Compose plugin, and `rsync` on the instance. Make sure the SSH user can run Docker commands.
2. Create a deployment directory, such as `/opt/spring-api-starter`, and put the Compose `.env` file in that directory. Set the required `MYSQL_DATABASE`, `MYSQL_USER`, `MYSQL_PASSWORD`, `MYSQL_ROOT_PASSWORD`, `JWT_SECRET`, `STRIPE_SECRET_KEY`, and `STRIPE_WEBHOOK_SECRET_KEY` values. Restrict the file with `chmod 600 .env`.
3. Create a dedicated SSH key pair for deployment and add its public key to the EC2 user's `~/.ssh/authorized_keys`.

### GitHub Actions settings

In the repository's **Settings → Secrets and variables → Actions**, add these repository secrets:

- `EC2_HOST`: the instance's public DNS name or IP address.
- `EC2_USER`: the Linux SSH user.
- `EC2_SSH_KEY`: the private half of the deployment key.
- `EC2_KNOWN_HOSTS`: the verified SSH host-key line for `EC2_HOST` (the hostname or IP must match exactly).

Add this repository variable:

- `EC2_DEPLOY_PATH`: the absolute path to the deployment directory, such as `/opt/spring-api-starter`.

Verify the EC2 host key fingerprint through a trusted channel before saving it as `EC2_KNOWN_HOSTS`; deploy fails early if this secret is missing or has no entry for `EC2_HOST`. Also keep SSH access restricted: do not open port 22 to everyone. GitHub-hosted runners use changing IP addresses, so use a self-hosted runner or AWS Systems Manager if you need to keep SSH closed to those runners.

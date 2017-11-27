#!/usr/bin/bash

__create_user() {
# Create a user to SSH into as.
useradd user
SSH_USERPASS=ins1234
echo -e "$SSH_USERPASS\n$SSH_USERPASS" | (passwd --stdin user)
echo ssh user password: $SSH_USERPASS
sed -i '/^root/a user ALL=(ALL) NOPASSWD:ALL' /etc/sudoers
}

# Call all functions
__create_user

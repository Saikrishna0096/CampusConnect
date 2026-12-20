
public void resetAdminPassword(String email, String newPassword) {

    if (newPassword == null || newPassword.isBlank()) {
        throw new RuntimeException("Password is required!");
    }

    Admin admin = adminRepository
            .findByEmail(email.trim().toLowerCase())
            .orElseThrow(() ->
                    new RuntimeException("Admin account not found!"));

    admin.setPassword(passwordEncoder.encode(newPassword));
    adminRepository.save(admin);
}

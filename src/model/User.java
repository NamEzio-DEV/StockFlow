package model;

public record User(Integer userId, int roleId, String roleName, String username, String passwordHash,
                   String fullName, String phone, boolean active) {
}

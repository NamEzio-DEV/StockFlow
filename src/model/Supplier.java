package model;

public record Supplier(Integer id, String code, String name, String phone, String email, String address,
                       boolean active) {
}

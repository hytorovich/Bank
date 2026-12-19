package ru.learning.bank.entities;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "clients")
public class Client {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, unique = true, length = 254)
    private String email;

    @Column(nullable = false)
    private Integer age;

    @Column(name = "password_hash", nullable = false, length = 255)
    private String passwordHash;

    @OneToMany(mappedBy = "client")
    private List<Account> accounts = new ArrayList<>();

    protected Client() {}

    public Client(String name, String email, Integer age, String passwordHash) {
        setName(name);
        setEmail(email);
        setAge(age);
        if (passwordHash == null || passwordHash.isBlank()) {
            throw new IllegalArgumentException("Хеш пароля обязателен");
        }
        this.passwordHash = passwordHash;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public Integer getAge() { return age; }

    public List<Account> getAccounts() {
        return List.copyOf(accounts);
    }

    public void setName(String name) {
        if (name == null || name.isBlank() || name.length() > 100) {
            throw new IllegalArgumentException("Некорректное имя");
        }
        this.name = name.strip();
    }

    public void setEmail(String email) {
        if (email == null || email.isBlank() || email.length() > 254) {
            throw new IllegalArgumentException("Некорректный email");
        }
        this.email = email;
    }

    public void setAge(Integer age) {
        if (age == null || age < 18 || age > 120) {
            throw new IllegalArgumentException("Возраст должен быть от 18 до 120");
        }
        this.age = age;
    }

    public Account openAccount(String name) {
        Account account = new Account(this, name);
        accounts.add(account);
        return account;
    }
}

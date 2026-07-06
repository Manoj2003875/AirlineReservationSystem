package com.manoj.ars.entity;

import java.io.Serial;
import java.io.Serializable;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.ManyToOne;
import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Data
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Getter
@Setter
@Entity
public class User  implements Serializable {


    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "user_id", unique = true)
    private int userId;

    @Size(max = 20)
    @NotBlank(message = "username is mandatory")
    @Column(unique = true)
    private String username;

    @Size(max = 40)
    @NotBlank(message = "email is mandatory")
    @Email(message = "enter valid email id")
    @Column(unique = true)
    private String email;

    @NotBlank(message = "password is mandatory")
    private String password;

    @ManyToOne
    private Role urole;





}
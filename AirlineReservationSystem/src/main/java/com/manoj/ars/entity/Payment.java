package com.manoj.ars.entity;

import java.time.LocalDateTime;
import java.util.Objects;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;

import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Getter
@Setter
@Table(name = "payments")
public class Payment {
    @Id
    @Column(name = "payment_id")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer paymentId;
    @Column(name = "account_number")
    @NotNull(message = "Account Number is mandatory")
    @Min(value=100000, message="Account Number should be atleast 6 digits and first digit should be more than zero")
    @Max(value=999999999, message="Account Number should be less than 10 digits ")
    private int accountNumber;
    @Column(name = "payment_amount")
    @NotNull(message="Please enter amount to Book Ticket")
    private float amount;
    @JsonFormat(pattern = "MM-dd-yyyy HH:mm:ss")

    @Column(name = "paid_date", nullable = false)
    private LocalDateTime paidDate;
    @Column(name = "payment_info")
    private String info;


    @Override
    public boolean equals(Object obj) {
        if (this == obj)
            return true;
        if (obj == null)
            return false;
        if (getClass() != obj.getClass())
            return false;
        Payment other = (Payment) obj;
        return Objects.equals(accountNumber, other.accountNumber) && Objects.equals(amount, other.amount)
                && Objects.equals(info, other.info)
                && Objects.equals(paidDate, other.paidDate) && Objects.equals(paymentId, other.paymentId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(accountNumber, amount, info,  paidDate, paymentId);
    }


}


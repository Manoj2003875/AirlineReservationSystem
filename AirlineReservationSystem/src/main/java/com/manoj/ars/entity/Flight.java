package com.manoj.ars.entity;

import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

import org.springframework.hateoas.RepresentationModel;

import java.time.LocalDateTime;
import java.util.Objects;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Getter
@Setter
@Table(name = "flights")
public class Flight extends RepresentationModel<Flight>
{
    @Id
    @Column(name = "flight_id")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer flightId;

    @Column(name = "flight_code", nullable = false, unique = true)
    private String flightCode;

    @Column(name = "source")
    @NotBlank(message = "Source is Mandatory")
    private String source;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime departureDateTime;

    @NotBlank(message = "Destination is Mandatory")
    private String destination;

    // @NotNull(message = "Arrival Date Time is Mandatory")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime arrivalDateTime;

    @NotNull(message="AvailableSeat is mandatory")
    private Integer availableSeat;

    @NotNull(message="Price is mandatory")
    private Float price;

    @NotNull(message="Capacity is mandatory")
    private Integer capacity;

    @Enumerated(EnumType.STRING)
    private Status status;

    @Override
    public boolean equals(Object obj) {
        if (this == obj)
            return true;
        if (obj == null)
            return false;
        if (getClass() != obj.getClass())
            return false;
        Flight other = (Flight) obj;
        return Objects.equals(arrivalDateTime, other.arrivalDateTime)
                && Objects.equals(availableSeat, other.availableSeat) && Objects.equals(capacity, other.capacity)
                && Objects.equals(departureDateTime, other.departureDateTime)
                && Objects.equals(destination, other.destination) && Objects.equals(price, other.price)
                && Objects.equals(flightCode, other.flightCode) && Objects.equals(flightId, other.flightId)
                && status == other.status;
    }
    @Override
    public int hashCode() {
        return Objects.hash(arrivalDateTime, availableSeat, capacity, departureDateTime, destination, price,
                flightCode, flightId,source, status);
    }

}

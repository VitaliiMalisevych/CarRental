package carrental.entity;

import carrental.enums.PaymentStatus;
import jakarta.persistence.*;

import java.math.BigDecimal;

@Entity
@Table(name = "payments")
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(optional = false)
    @JoinColumn(name = "rental_id",
            nullable = false, unique = true)
    private Rental rental;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PaymentStatus status;

    public Payment() {
    }

    public Payment(Rental rental, BigDecimal amount,
                   PaymentStatus status) {
        this.rental = rental;
        this.amount = amount;
        this.status = status;
    }

    public Long getId() {
        return id;
    }

    public Rental getRental() {
        return rental;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public PaymentStatus getStatus() {
        return status;
    }
}
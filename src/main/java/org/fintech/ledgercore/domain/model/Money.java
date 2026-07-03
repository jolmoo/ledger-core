package org.fintech.ledgercore.domain.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

public class Money {

    private final BigDecimal amount;
    private final String currency;


    public Money(BigDecimal am, String curr){
        this.amount = Objects.requireNonNull(am,"Amount cant be null")
                .setScale(2, RoundingMode.HALF_EVEN);
        this.currency = Objects.requireNonNull(curr,"Currency cant be null");
    }

    public static Money euros(BigDecimal amount){
        return new Money(amount,"EUR");
    }

    public BigDecimal getAmount(){
        return amount;
    }

    public String getCurrency(){
        return currency;
    }

    public Money subtract(Money o){
        validateSameCurrency(o);
        return new Money(this.amount.subtract(o.amount), this.currency);
    }

    public Money add(Money o){
        validateSameCurrency(o);
        return new Money(this.amount.add(o.amount), this.currency);
    }

    public boolean isLessThan(Money o){
        validateSameCurrency(o);
        return this.amount.compareTo(o.amount) < 0;
    }

    public void validateSameCurrency(Money o){
        if(!this.currency.equals(o.currency)){
            throw new IllegalArgumentException("You cannot trade different currencies: "+ this.currency + " vs " + o.currency);
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Money money = (Money) o;
        return amount.compareTo(money.amount) == 0 && currency.equals(money.currency);
    }

    @Override
    public int hashCode() {
        return Objects.hash(amount, currency);
    }

    @Override
    public String toString() {
        return amount + " " + currency;
    }


}

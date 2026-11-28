package com.voyagecraft.payment;
import jakarta.persistence.*;
@Entity @Table(name="payments")
public class Payment {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long paymentId;
 private Long bookingId; private double amount; private String status;
 public Payment(){} public Payment(Long b,double a,String s){bookingId=b;amount=a;status=s;}
 public Long getPaymentId(){return paymentId;} public Long getBookingId(){return bookingId;}
 public double getAmount(){return amount;} public String getStatus(){return status;}
 public void setPaymentId(Long v){paymentId=v;} public void setBookingId(Long v){bookingId=v;}
 public void setAmount(double v){amount=v;} public void setStatus(String v){status=v;}
}
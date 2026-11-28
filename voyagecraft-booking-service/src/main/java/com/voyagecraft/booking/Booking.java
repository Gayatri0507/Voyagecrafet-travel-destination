package com.voyagecraft.booking;
import jakarta.persistence.*;
@Entity @Table(name="bookings")
public class Booking {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long bookingId;
 private String userId; private Long packageId; private String status;
 public Booking(){} public Booking(String u,Long p,String s){userId=u;packageId=p;status=s;}
 public Long getBookingId(){return bookingId;} public void setBookingId(Long v){bookingId=v;}
 public String getUserId(){return userId;} public void setUserId(String v){userId=v;}
 public Long getPackageId(){return packageId;} public void setPackageId(Long v){packageId=v;}
 public String getStatus(){return status;} public void setStatus(String v){status=v;}
}
package com.voyagecraft.packageservice;
import jakarta.persistence.*;
@Entity @Table(name="travel_packages")
public class TravelPackage {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long packageId;
 private String destination; private double price; private int availability;
 public TravelPackage(){}
 public TravelPackage(String d,double p,int a){destination=d;price=p;availability=a;}
 public Long getPackageId(){return packageId;} public void setPackageId(Long v){packageId=v;}
 public String getDestination(){return destination;} public void setDestination(String v){destination=v;}
 public double getPrice(){return price;} public void setPrice(double v){price=v;}
 public int getAvailability(){return availability;} public void setAvailability(int v){availability=v;}
}
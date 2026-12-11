package com.hospital.util;
import java.time.LocalDate;
public final class Validation {
 private Validation(){}
 public static String required(String value,String label){
  if(value==null||value.trim().isEmpty()) return label+" is required";
  return null;
 }
 public static boolean validPhone(String value){return value!=null && value.matches("[+0-9() .-]{7,20}");}
 public static boolean validDate(String value){
  try{return LocalDate.parse(value)!=null;}catch(Exception e){return false;}
 }
}

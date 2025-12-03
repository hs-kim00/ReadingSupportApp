package com.example.readingsupportapp.structure;

import java.io.Serializable;

public class BookReview implements Serializable {
    private int ratingId, bookId;
    private float ratingScore;
    private String beforeReading, afterReading;

    public BookReview() {
    }

    public void setRatingId(int ratingId) {this.ratingId = ratingId;}
    public void setBookId(int bookId) {this.bookId = bookId;}
    public void setRatingScore(float ratingScore) {this.ratingScore = ratingScore;}
    public void setBeforeReading(String beforeReading) {this.beforeReading = beforeReading;}
    public void setAfterReading(String afterReading) {this.afterReading = afterReading;}

    public int getRatingId() {return ratingId;}
    public float getRatingScore() {return ratingScore;}
    public String getBeforeReading() {return beforeReading;}
    public String getAfterReading() {return afterReading;}
}

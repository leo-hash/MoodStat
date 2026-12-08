package moodstat.database.entities;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.Index;
import androidx.room.PrimaryKey;

import java.time.LocalDate;

@Entity(
        tableName = "daily_report",
        indices = {@Index(value = "date", unique = true)}
)
public class DailyReportEntity {
    @PrimaryKey(autoGenerate = true)
    private long id;
    private float moodValue;
    private float productivityValue;
    private LocalDate date;

    @Ignore
    private static final float epsilon = 0.00001F;


    public DailyReportEntity(long id, float moodValue, float productivityValue, LocalDate date){
        this(moodValue, productivityValue, date);
        this.setId(id);
    }

    @Ignore
    public DailyReportEntity(float moodValue, float productivityValue, LocalDate date){

        if ( 0.0 - epsilon >= moodValue || moodValue >= 100.0 + epsilon){
            throw new IllegalArgumentException(
                    "Illegal moodValue, should be 0 < moodValue < 100: " + moodValue);
        }

        if ( 0.0 - epsilon >= productivityValue || productivityValue >= 100.0 + epsilon){
            throw new IllegalArgumentException(
                    "Illegal productivityValue, should be 0 < productivityValue < 100: " + productivityValue);
        }

        this.moodValue = moodValue;
        this.productivityValue = productivityValue;
        this.date = date;
    }

    @NonNull
    @Override
    public String toString(){
        return "DailyReportEntity: {" +
                "id: " + id + ", " +
                "moodValue: " + moodValue + ", " +
                "productivityValue: " + productivityValue + ", " +
                "date: " + date +
                "}";
    }

    public long getId() {
        return id;
    }

    public float getMoodValue() {
        return moodValue;
    }

    public float getProductivityValue() {
        return productivityValue;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setId(long id) {
        this.id = id;
    }

    public void setMoodValue(float moodValue) {
        if ( 0.0 - epsilon >= moodValue || moodValue >= 100.0 + epsilon){
            throw new IllegalArgumentException(
                    "Illegal moodValue, should be 0 < moodValue < 100: " + moodValue);
        }

        this.moodValue = moodValue;
    }

    public void setProductivityValue(float productivityValue) {
        if ( 0.0 - epsilon >= productivityValue || productivityValue >= 100.0 + epsilon){
            throw new IllegalArgumentException(
                    "Illegal productivityValue, should be 0 < productivityValue < 100: " + productivityValue);
        }

        this.productivityValue = productivityValue;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }
}

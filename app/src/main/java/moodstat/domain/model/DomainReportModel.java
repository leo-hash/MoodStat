package moodstat.domain.model;

import androidx.annotation.NonNull;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class DomainReportModel {
    private static final float epsilon = 0.00001F;

    private long id = 0;
    private LocalDate date;
    private Float moodValue = 50.0F;
    private Float prodValue  = 50.0F;;
    private List<DomainTextModel> moodTexts = new ArrayList<>();
    private List<DomainTextModel> prodTexts = new ArrayList<>();


    public DomainReportModel(LocalDate date){
        this.date = date;
    }

    public DomainReportModel(LocalDate date, float moodValue, float prodValue){
        this(date);
        this.setMoodValue(moodValue);
        this.setProdValue(prodValue);
    }

    public DomainReportModel(long id, LocalDate date, float moodValue, float prodValue){
        this(date, moodValue, prodValue);
        this.id = id;
    }
    public DomainReportModel(LocalDate date,
                             float moodValue,
                             float prodValue,
                             List<DomainTextModel> moodTexts,
                             List<DomainTextModel> productivityTexts){
        this(date, moodValue, prodValue);
        this.moodTexts = moodTexts;
        this.prodTexts = productivityTexts;
    }

    public DomainReportModel(long id,
                             LocalDate date,
                             float moodValue,
                             float prodValue,
                             List<DomainTextModel> moodTexts,
                             List<DomainTextModel> productivityText){
        this(date, moodValue, prodValue, moodTexts, productivityText);
        this.id = id;
    }

    @NonNull
    @Override
    public String toString() {
        return "DomainReportModel{" +
                "id=" + id +
                ", date=" + date +
                ", moodValue=" + moodValue +
                ", prodValue=" + prodValue +
                ", moodTexts=" + moodTexts +
                ", prodTexts=" + prodTexts +
                '}';
    }

    public void addMoodTextItem(DomainTextModel newMoodText){
        moodTexts.add(newMoodText);
    }

    public void addProdTextItem(DomainTextModel newProdText){
        prodTexts.add(newProdText);
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public Float getMoodValue() {
        return moodValue;
    }

    public void setMoodValue(float moodValue) {
        if ( 0.0 - epsilon >= moodValue || moodValue >= 100.0 + epsilon){
            throw new IllegalArgumentException(
                    "Illegal moodValue, should be 0 < moodValue < 100: " + moodValue);
        }
        this.moodValue = moodValue;
    }

    public Float getProdValue() {
        return prodValue;
    }

    public void setProdValue(float prodValue) {
        if ( 0.0 - epsilon >= prodValue || prodValue >= 100.0 + epsilon){
            throw new IllegalArgumentException(
                    "Illegal productivityValue, should be 0 < productivityValue < 100: " + prodValue);
        }
        this.prodValue = prodValue;
    }

    public List<DomainTextModel> getMoodTexts() {
        return moodTexts;
    }

    public void setMoodTexts(List<DomainTextModel> moodTexts) {
        this.moodTexts = moodTexts;
    }

    public List<DomainTextModel> getProdTexts() {
        return prodTexts;
    }

    public void setProdTexts(List<DomainTextModel> prodTexts) {
        this.prodTexts = prodTexts;
    }
}

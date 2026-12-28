package moodstat.ui.viewmodels;

import androidx.annotation.NonNull;

import java.time.LocalDate;

public class ReportInputModel {
    long id = 0;
    LocalDate date;
    TextInputModel moodInput;
    TextInputModel prodInput;

    public ReportInputModel(LocalDate date){
        this.date = date;
    }

    public ReportInputModel(long id, LocalDate date){
        this(date);
        this.id = id;
    }

    public ReportInputModel(LocalDate date, TextInputModel moodInput, TextInputModel prodInput){
        this(date);
        this.moodInput = moodInput;
        this.prodInput = prodInput;
    }

    public ReportInputModel(long id, LocalDate date, TextInputModel moodInput, TextInputModel prodInput){
        this(date, moodInput, prodInput);
        this.id = id;
    }

    @NonNull
    @Override
    public String toString() {
        return "ReportInputModel{" +
                "id=" + id +
                ", date=" + date +
                ", moodInput=" + moodInput +
                ", prodInput=" + prodInput +
                '}';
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

    public TextInputModel getMoodInput() {
        return moodInput;
    }

    public void setMoodInput(TextInputModel moodInput) {
        this.moodInput = moodInput;
    }

    public TextInputModel getProdInput() {
        return prodInput;
    }

    public void setProdInput(TextInputModel prodInput) {
        this.prodInput = prodInput;
    }
}

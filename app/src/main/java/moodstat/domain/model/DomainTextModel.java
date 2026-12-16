package moodstat.domain.model;

import androidx.annotation.NonNull;

import java.util.Objects;

public class DomainTextModel {
    private long id = 0;
    private String text;

    public DomainTextModel(long id, String text){
        this.id = id;
        this.text = text;
    }

    public DomainTextModel(String text){
        this.text = text;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    @NonNull
    @Override
    public String toString() {
        return "ReportTextModel{" +
                "id=" + id +
                ", text='" + text + '\'' +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        DomainTextModel that = (DomainTextModel) o;
        return id == that.id && Objects.equals(text, that.text);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, text);
    }
}

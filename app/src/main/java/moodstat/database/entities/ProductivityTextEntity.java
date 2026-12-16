package moodstat.database.entities;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Ignore;
import androidx.room.Index;
import androidx.room.PrimaryKey;

import java.util.Objects;

@Entity(
        tableName = "productivity_text",
        foreignKeys = @ForeignKey(
                entity = DailyReportEntity.class,
                parentColumns = "id",
                childColumns = "dailyReportId",
                onDelete = ForeignKey.CASCADE
        ),
        indices = {@Index("dailyReportId")}
)
public class ProductivityTextEntity implements TextEntity {
    @PrimaryKey(autoGenerate = true)
    private long id;
    private long dailyReportId;
    private String text;

    public ProductivityTextEntity(long id, long dailyReportId, String text){
        this(dailyReportId, text);
        this.setId(id);
    }

    @Ignore
    public ProductivityTextEntity(long dailyReportId, String text){
        this.dailyReportId = dailyReportId;
        this.text = text;
    }

    @NonNull
    @Override
    public String toString(){
        return "ProductivityTextEntity: {" +
                "id: " + id + ", " +
                "dailyReportId: " + dailyReportId + ", " +
                "text: " + text +
                "}";
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        ProductivityTextEntity that = (ProductivityTextEntity) o;
        return id == that.id && dailyReportId == that.dailyReportId && Objects.equals(text, that.text);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, dailyReportId, text);
    }

    public long getId() {
        return id;
    }

    public long getDailyReportId() {
        return dailyReportId;
    }

    public String getText() {
        return text;
    }

    public void setId(long id) {
        this.id = id;
    }

    public void setDailyReportId(long dailyReportId) {
        this.dailyReportId = dailyReportId;
    }

    public void setText(String text) {
        this.text = text;
    }
}



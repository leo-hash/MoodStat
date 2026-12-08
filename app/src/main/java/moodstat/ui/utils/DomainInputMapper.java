package moodstat.ui.utils;

import android.util.Log;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import moodstat.domain.model.DomainReportModel;
import moodstat.domain.model.DomainTextModel;
import moodstat.ui.viewmodel.ReportInputModel;
import moodstat.ui.viewmodel.TextInputModel;

public class DomainInputMapper {

    public static ReportInputModel domainToInputModel(DomainReportModel domain){

        TextInputModel mood = new TextInputModel(domain.getMoodValue());
        mood.setTexts( domainListToInputList(domain.getMoodTexts()) );

        TextInputModel prod = new TextInputModel(domain.getProdValue());
        prod.setTexts( domainListToInputList(domain.getProdTexts()) );

        return new ReportInputModel(
                domain.getId(),
                domain.getDate(),
                mood,
                prod);
    }

    public static DomainReportModel inputToDomainModel(ReportInputModel input){
        DomainReportModel domain = new DomainReportModel(
                input.getId(),
                input.getDate(),
                input.getMoodInput().getSliderValue(),
                input.getProdInput().getSliderValue());

        domain.setMoodTexts( inputListToDomainList( input.getMoodInput().getTexts()));
        domain.setProdTexts( inputListToDomainList( input.getProdInput().getTexts()));

        return domain;
    }

    private static List<TextInputModel.InputText> domainListToInputList(List<DomainTextModel> domainTexts){
        List<TextInputModel.InputText> inputTexts = new ArrayList<>();

        for (DomainTextModel text : domainTexts) {
            inputTexts.add(new TextInputModel.InputText( text.getId(), text.getText()));
        }

        return inputTexts;
    }

    private static List<DomainTextModel> inputListToDomainList(List<TextInputModel.InputText> inputTexts){
        List<DomainTextModel> domainTexts = new ArrayList<>();

        for (TextInputModel.InputText text: inputTexts) {
            if (text.getDatabaseId() < 0){
                // change negative id (for UI to avoid duplication bug) to valid id
                text.setDb_id(0);
            }
            domainTexts.add(new DomainTextModel(text.getDatabaseId(), text.getText()));
        }

        return domainTexts;
    }
}

package moodstat.ui.utils;

import java.util.ArrayList;
import java.util.List;

import moodstat.domain.model.DomainReportModel;
import moodstat.domain.model.DomainTextModel;
import moodstat.ui.viewmodels.ReportInputModel;
import moodstat.ui.viewmodels.TextInputModel;

public class DomainInputMapper {


    public static List<ReportInputModel> domainToInputModel(List<DomainReportModel> domainList){
        List<ReportInputModel> inputList = new ArrayList<>();

        for (DomainReportModel domainModel: domainList) {
            inputList.add(domainToInputModel(domainModel));
        }

        return inputList;
    }

    public static ReportInputModel domainToInputModel(DomainReportModel domain){

        TextInputModel mood = new TextInputModel(domain.getMoodValue());
        mood.setTexts( domainTextsToInputTexts(domain.getMoodTexts()) );

        TextInputModel prod = new TextInputModel(domain.getProdValue());
        prod.setTexts( domainTextsToInputTexts(domain.getProdTexts()) );

        return new ReportInputModel(
                domain.getId(),
                domain.getDate(),
                mood,
                prod);
    }


    public static List<DomainReportModel> inputToDomainModel(List<ReportInputModel> inputList){
        List<DomainReportModel> domainList = new ArrayList<>();

        for (ReportInputModel inputModel: inputList) {
            domainList.add(inputToDomainModel(inputModel));
        }

        return domainList;
    }


    public static DomainReportModel inputToDomainModel(ReportInputModel input){
        DomainReportModel domain = new DomainReportModel(
                input.getId(),
                input.getDate(),
                input.getMoodInput().getSliderValue(),
                input.getProdInput().getSliderValue());

        domain.setMoodTexts( inputTextsToDomainTexts( input.getMoodInput().getTexts()));
        domain.setProdTexts( inputTextsToDomainTexts( input.getProdInput().getTexts()));

        return domain;
    }

    private static List<TextInputModel.InputText> domainTextsToInputTexts(List<DomainTextModel> domainTexts){
        List<TextInputModel.InputText> inputTexts = new ArrayList<>();

        for (DomainTextModel text : domainTexts) {
            inputTexts.add(new TextInputModel.InputText( text.getId(), text.getText()));
        }

        return inputTexts;
    }

    private static List<DomainTextModel> inputTextsToDomainTexts(List<TextInputModel.InputText> inputTexts){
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

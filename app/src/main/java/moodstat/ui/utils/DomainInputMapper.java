package moodstat.ui.utils;

import java.util.ArrayList;
import java.util.List;

import moodstat.domain.model.DomainReportModel;
import moodstat.domain.model.DomainTextModel;
import moodstat.ui.viewmodel.ReportInputModel;
import moodstat.ui.viewmodel.TextInputModel;

public class DomainInputMapper {

    public ReportInputModel domainToInputModel(DomainReportModel domain){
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

    public DomainReportModel inputToDomainModel(ReportInputModel input){
        DomainReportModel domain = new DomainReportModel(
                input.getId(),
                input.getDate(),
                input.getMoodInput().getSliderValue(),
                input.getProdInput().getSliderValue());

        domain.setMoodTexts( inputListToDomainList( input.getMoodInput().getTexts()));
        domain.setProdTexts( inputListToDomainList( input.getProdInput().getTexts()));

        return domain;
    }

    private List<TextInputModel.InputText> domainListToInputList(List<DomainTextModel> domainTexts){
        List<TextInputModel.InputText> inputTexts = new ArrayList<>();

        for (DomainTextModel text : domainTexts) {
            inputTexts.add(new TextInputModel.InputText( text.getId(), text.getText()));
        }

        return inputTexts;
    }

    private List<DomainTextModel> inputListToDomainList(List<TextInputModel.InputText> inputTexts){
        List<DomainTextModel> domainTexts = new ArrayList<>();

        for (TextInputModel.InputText text: inputTexts) {
            domainTexts.add(new DomainTextModel(text.getDatabaseId(), text.getText()));
        }

        return domainTexts;
    }
}

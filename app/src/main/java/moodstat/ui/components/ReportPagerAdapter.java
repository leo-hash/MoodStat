package moodstat.ui.components;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import moodstat.ui.activities.daily_report.DailyReportFragment;
import moodstat.ui.viewmodels.ReportInputModel;

public class ReportPagerAdapter extends FragmentStateAdapter {

    private List<ReportInputModel> reports = new ArrayList<>();

    public ReportPagerAdapter(FragmentActivity activity){
        super(activity);
    }

    @NotNull
    @Override
    public Fragment createFragment(int position){
        return DailyReportFragment.newInstance(
                reports.get(position).getId()
        );
    }


    @Override
    public int getItemCount(){
        return reports.size();
    }

    public void updateData(List<ReportInputModel> reports){
        this.reports = new ArrayList<>(reports);
        notifyDataSetChanged();
    }


}

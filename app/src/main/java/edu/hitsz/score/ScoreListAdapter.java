package edu.hitsz.score;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import edu.hitsz.R;

public class ScoreListAdapter extends BaseAdapter {

    public interface OnDeleteClickListener {
        void onDelete(ScoreRecord record);
    }

    private final LayoutInflater inflater;
    private final List<ScoreRecord> data = new ArrayList<>();
    private final OnDeleteClickListener deleteClickListener;

    public ScoreListAdapter(Context context, OnDeleteClickListener deleteClickListener) {
        this.inflater = LayoutInflater.from(context);
        this.deleteClickListener = deleteClickListener;
    }

    public void setData(List<ScoreRecord> records) {
        data.clear();
        if (records != null) data.addAll(records);
        Collections.sort(data, new Comparator<ScoreRecord>() {
            @Override
            public int compare(ScoreRecord a, ScoreRecord b) {
                // 分数降序
                int scoreCmp = Integer.compare(b.getScore(), a.getScore());
                if (scoreCmp != 0) return scoreCmp;
                // 时间降序（字符串时间格式 yyyy-MM-dd HH:mm:ss 可直接比较）
                String ta = a.getRecordTime() == null ? "" : a.getRecordTime();
                String tb = b.getRecordTime() == null ? "" : b.getRecordTime();
                return tb.compareTo(ta);
            }
        });
        notifyDataSetChanged();
    }

    public ScoreRecord getItemAt(int position) {
        return (ScoreRecord) getItem(position);
    }

    @Override
    public int getCount() {
        return data.size();
    }

    @Override
    public Object getItem(int position) {
        return data.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    static class ViewHolder {
        TextView tvRank;
        TextView tvName;
        TextView tvScore;
        TextView tvTime;
        MaterialButton btnDelete;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder h;
        if (convertView == null) {
            convertView = inflater.inflate(R.layout.item_rank_record, parent, false);
            h = new ViewHolder();
            h.tvRank = convertView.findViewById(R.id.tv_rank);
            h.tvName = convertView.findViewById(R.id.tv_name);
            h.tvScore = convertView.findViewById(R.id.tv_score);
            h.tvTime = convertView.findViewById(R.id.tv_time);
            h.btnDelete = convertView.findViewById(R.id.btn_delete_record);
            convertView.setTag(h);
        } else {
            h = (ViewHolder) convertView.getTag();
        }

        final ScoreRecord r = data.get(position);
        h.tvRank.setText(String.valueOf(position + 1));
        h.tvName.setText(r.getPlayerName() == null ? "" : r.getPlayerName());
        h.tvScore.setText(String.valueOf(r.getScore()));
        h.tvTime.setText(r.getRecordTime() == null ? "" : r.getRecordTime());

        h.btnDelete.setOnClickListener(v -> {
            if (deleteClickListener != null) deleteClickListener.onDelete(r);
        });

        return convertView;
    }
}


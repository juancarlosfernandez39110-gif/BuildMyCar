package com.buildmycar.app.homologation;

import android.content.Context;

import androidx.annotation.Nullable;

import com.buildmycar.app.R;

import java.util.stream.Collectors;

/** Textos de la guía para una pieza. Con topic null, la guía no la reconoce. */
public final class TopicText {

    private TopicText() {
    }

    static String level(Context context, @Nullable Topic topic) {
        return context.getString(topic == null ? R.string.homologation_ask : topic.level().label);
    }

    /** Todo lo que dice la guía. */
    static String full(Context context, @Nullable Topic topic) {
        if (topic == null) {
            return context.getString(R.string.homologation_unknown);
        }
        StringBuilder text = new StringBuilder(level(context, topic)).append("\n\n").append(topic.summary());
        topic.notes().forEach(note -> text.append("\n\n• ").append(note));
        if (!topic.papers().isEmpty()) {
            text.append("\n\n").append(context.getString(topic.level() == HomologationLevel.REFORM
                    ? R.string.homologation_papers : R.string.homologation_papers_if));
            topic.papers().forEach(paper -> text.append("\n\n• ")
                    .append(context.getString(R.string.homologation_paper, paper.name(), paper.help())));
        }
        if (!topic.codes().isEmpty()) {
            text.append("\n\n").append(context.getString(R.string.homologation_codes,
                    String.join(", ", topic.codes())));
        }
        return text.toString();
    }

    /** Aviso breve para la ficha de una pieza. */
    public static String brief(Context context, @Nullable Topic topic) {
        String text = context.getString(R.string.homologation_brief, level(context, topic),
                topic == null ? context.getString(R.string.homologation_unknown) : topic.summary());
        if (topic != null && !topic.papers().isEmpty()) {
            String papers = topic.papers().stream().map(paper -> paper.name().toLowerCase())
                    .collect(Collectors.joining(", "));
            text += "\n\n" + context.getString(topic.level() == HomologationLevel.REFORM
                    ? R.string.homologation_brief_papers : R.string.homologation_brief_papers_if, papers);
        }
        return text + "\n\n" + context.getString(R.string.homologation_brief_notice);
    }
}

package com.rest.server.domain.studygroup.workspace.service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

import org.springframework.stereotype.Component;

@Component
public class StudyGroupScheduleParser {

    private static final Pattern WEEK_HEADING = Pattern.compile("^##\\s+(\\d{4}-\\d{2}-\\d{2})");
    private static final Pattern DIVIDER_CELL = Pattern.compile("^:?-{3,}:?$");

    public List<StudyGroupScheduleProblem> parseProblems(String source) {
        Map<String, List<ScheduleRow>> weeks = new LinkedHashMap<>();
        List<ScheduleRow> currentRows = null;

        for (String rawLine : source.split("\\n")) {
            String line = rawLine.trim();
            var heading = WEEK_HEADING.matcher(line);
            if (heading.find()) {
                String weekStart = weekStart(heading.group(1));
                currentRows = weeks.computeIfAbsent(weekStart, ignored -> new ArrayList<>());
                continue;
            }

            if (currentRows == null || !line.startsWith("|")) {
                continue;
            }

            List<String> cells = splitTableRow(line);
            if (isHeaderOrDivider(cells)) {
                continue;
            }
            currentRows.add(new ScheduleRow(
                    cell(cells, 0), cell(cells, 1), cell(cells, 2), cell(cells, 3)));
        }

        Map<String, StudyGroupScheduleProblem> problems = new LinkedHashMap<>();
        weeks.entrySet().stream()
                .sorted(Map.Entry.<String, List<ScheduleRow>>comparingByKey().reversed())
                .forEach(entry -> entry.getValue().stream()
                        .sorted(Comparator.comparing(ScheduleRow::date, this::compareDates))
                        .forEach(row -> addProblem(problems, row)));
        return List.copyOf(problems.values());
    }

    private void addProblem(Map<String, StudyGroupScheduleProblem> problems, ScheduleRow row) {
        String title = row.title().trim();
        if (title.isEmpty()) {
            return;
        }
        String url = row.url().trim();
        String key = url.isEmpty() ? "problem:" + row.date().trim() + ":" + title : "url:" + url;
        problems.putIfAbsent(key, new StudyGroupScheduleProblem(key, title));
    }

    private int compareDates(String left, String right) {
        if (left.isEmpty()) return right.isEmpty() ? 0 : 1;
        if (right.isEmpty()) return -1;
        return left.compareTo(right);
    }

    private String weekStart(String date) {
        try {
            return LocalDate.parse(date)
                    .with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
                    .toString();
        } catch (java.time.format.DateTimeParseException exception) {
            return date;
        }
    }

    private boolean isHeaderOrDivider(List<String> cells) {
        return !cells.isEmpty() && ("날짜".equals(cells.getFirst())
                || cells.stream().allMatch(cell -> DIVIDER_CELL.matcher(cell).matches()));
    }

    private List<String> splitTableRow(String line) {
        String body = line.startsWith("|") ? line.substring(1) : line;
        if (body.endsWith("|") && !body.endsWith("\\|")) {
            body = body.substring(0, body.length() - 1);
        }

        List<String> cells = new ArrayList<>();
        StringBuilder cell = new StringBuilder();
        for (int index = 0; index < body.length(); index += 1) {
            char character = body.charAt(index);
            if (character == '\\' && index + 1 < body.length() && body.charAt(index + 1) == '|') {
                cell.append('|');
                index += 1;
            } else if (character == '|') {
                cells.add(cell.toString().trim());
                cell.setLength(0);
            } else {
                cell.append(character);
            }
        }
        cells.add(cell.toString().trim());
        return cells;
    }

    private String cell(List<String> cells, int index) {
        return index < cells.size() ? cells.get(index) : "";
    }

    private record ScheduleRow(String date, String algorithm, String title, String url) {
    }
}

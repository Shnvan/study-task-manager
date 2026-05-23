package studytaskmanager.studytaskmanager.models;

public class StudyTask {
    private final int id;
    private final int userId;
    private final Integer subjectId;
    private final String subjectName;
    private final String title;
    private final String description;
    private final String deadline;
    private final String status;

    public StudyTask(int id, int userId, Integer subjectId, String subjectName, String title, String description, String deadline, String status) {
        this.id = id;
        this.userId = userId;
        this.subjectId = subjectId;
        this.subjectName = subjectName == null ? "No subject" : subjectName;
        this.title = title;
        this.description = description == null ? "" : description;
        this.deadline = deadline == null ? "" : deadline;
        this.status = status;
    }

    public int getId() {
        return id;
    }

    public int getUserId() {
        return userId;
    }

    public Integer getSubjectId() {
        return subjectId;
    }

    public String getSubjectName() {
        return subjectName;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getDeadline() {
        return deadline;
    }

    public String getStatus() {
        return status;
    }
}

package data;

public record NewRequestData(String title, String category, Priority priority) {
    public static Builder builder() {
        return new Builder();
    }

    public static final class Builder {
        private String title = "Road surface damage";
        private String category = "Roads & Infrastructure";
        private Priority priority = Priority.MEDIUM;

        public Builder title(String title) {
            this.title = title;
            return this;
        }

        public Builder category(String category) {
            this.category = category;
            return this;
        }

        public Builder priority(Priority priority) {
            this.priority = priority;
            return this;
        }

        public NewRequestData build() {
            return new NewRequestData(title, category, priority);
        }
    }
}
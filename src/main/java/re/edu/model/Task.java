package re.edu.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class Task {
        private Long id;
        private String title;
        private String description;
        private Priority priority;
        private Long assignedTo;
    }


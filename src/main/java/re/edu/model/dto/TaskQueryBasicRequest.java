package re.edu.model.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class TaskQueryBasicRequest {
    private String keyword;
    private String field;
    private String priority;

    private String compareType;

    private String sortField;
    private String sortDir;

    private Integer page;
    private Integer size;



}

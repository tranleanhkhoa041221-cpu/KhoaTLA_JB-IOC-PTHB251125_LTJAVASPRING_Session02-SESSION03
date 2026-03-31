package re.edu.model.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class TaskQueryAdvancedRequest {
    private List<String> keywords;
    private List<String> fields;
    private List<String> priorities;

    private String matchType;
    private String compareType;

    private List<String> sortFields;
    private List<String> sortDirs;

    private Integer page;
    private Integer size;

}


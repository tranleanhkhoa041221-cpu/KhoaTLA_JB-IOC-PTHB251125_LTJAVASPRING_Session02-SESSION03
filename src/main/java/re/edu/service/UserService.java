package re.edu.service;

import re.edu.model.User;
import re.edu.model.dto.PageResponse;
import re.edu.model.dto.UserQueryAdvancedRequest;
import re.edu.model.dto.UserQueryBasicRequest;

import java.util.List;
import java.util.Map;

public interface UserService {
    List<User> findAll();
    User findById(long id);
    User save(User user);
    User update(long id, User user);
    User patch(long id, Map<String, Object> fields);
    User delete(long id);
    PageResponse<User> queryAdvanced(UserQueryAdvancedRequest req);
    PageResponse<User> queryBasic(UserQueryBasicRequest req);

}

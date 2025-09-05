package supbo.restaurant.userservice.service.user;

import supbo.restaurant.userservice.dto.request.UserRequest;
import supbo.restaurant.userservice.dto.response.UserResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface UserService {

    UserResponse createUser(UserRequest request);
    UserResponse getUserById(Long id);
    UserResponse getUserWithOrders(Long id);
    UserResponse updateUser(Long id, UserRequest request);
    void deleteUser(Long id);
    List<UserResponse> getAllUsers();
    Page<UserResponse> getAllUsers(Pageable pageable);
    List<UserResponse> searchUsers(String keyword);
}
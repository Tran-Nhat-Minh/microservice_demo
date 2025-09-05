package supbo.restaurant.userservice.service.user;

import supbo.restaurant.userservice.client.OrderClient;
import supbo.restaurant.userservice.dto.request.UserRequest;
import supbo.restaurant.userservice.dto.response.OrderResponse;
import supbo.restaurant.userservice.dto.response.UserResponse;
import supbo.restaurant.userservice.model.User;
import supbo.restaurant.userservice.exception.DuplicateEmailException;
import supbo.restaurant.userservice.exception.UserNotFoundException;
import supbo.restaurant.userservice.repository.UserRepository;
import supbo.restaurant.userservice.service.user.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final OrderClient orderClient;

    @Override
    public UserResponse createUser(UserRequest request) {
        log.info("Creating user with email: {}", request.getEmail());

        // Check if email already exists
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateEmailException("Email đã tồn tại: " + request.getEmail());
        }

        User user = User.builder()
                .fullName(request.getFullName())  // Đổi từ getName()
                .username(request.getUsername())  // Thêm mới
                .passwordHash(request.getPassword()) // Thêm mới
                .email(request.getEmail())
                .phone(request.getPhone())
                .birthDate(request.getBirthDate()) // Thêm mới
                .build();

        User savedUser = userRepository.save(user);
        log.info("User created successfully with id: {}", savedUser.getId());

        return mapToResponse(savedUser, null);
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse getUserById(Long id) {
        log.info("Getting user by id: {}", id);

        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("Không tìm thấy user với id: " + id));

        return mapToResponse(user, null);
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse getUserWithOrders(Long id) {
        log.info("Getting user with orders by id: {}", id);

        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("Không tìm thấy user với id: " + id));

        try {
            // Call Order Service to get orders
            List<OrderResponse> orders = orderClient.getOrdersByCustomerId(id);
            log.info("Found {} orders for user {}", orders.size(), id);

            return mapToResponse(user, orders);
        } catch (Exception e) {
            log.error("Error fetching orders for user {}: {}", id, e.getMessage());
            return mapToResponse(user, List.of());
        }
    }

    @Override
    public UserResponse updateUser(Long id, UserRequest request) {
        log.info("Updating user with id: {}", id);

        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("Không tìm thấy user với id: " + id));

        // Check email duplication if email is changed
        if (!user.getEmail().equals(request.getEmail()) &&
                userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateEmailException("Email đã tồn tại: " + request.getEmail());
        }

        user.setFullName(request.getFullName());
        user.setEmail(request.getEmail());
        user.setPhone(request.getPhone());

        User updatedUser = userRepository.save(user);
        log.info("User updated successfully with id: {}", updatedUser.getId());

        return mapToResponse(updatedUser, null);
    }

    @Override
    public void deleteUser(Long id) {
        log.info("Deleting user with id: {}", id);

        if (!userRepository.existsById(id)) {
            throw new UserNotFoundException("Không tìm thấy user với id: " + id);
        }

        userRepository.deleteById(id);
        log.info("User deleted successfully with id: {}", id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserResponse> getAllUsers() {
        log.info("Getting all users");

        return userRepository.findAll().stream()
                .map(user -> mapToResponse(user, null))
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public Page<UserResponse> getAllUsers(Pageable pageable) {
        log.info("Getting all users with pagination: {}", pageable);

        return userRepository.findAll(pageable)
                .map(user -> mapToResponse(user, null));
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserResponse> searchUsers(String keyword) {
        log.info("Searching users with keyword: {}", keyword);

        return userRepository.searchByKeyword(keyword).stream()
                .map(user -> mapToResponse(user, null))
                .collect(Collectors.toList());
    }

    private UserResponse mapToResponse(User user, List<OrderResponse> orders) {
        return UserResponse.builder()
                .id(user.getId())
                .fullName(user.getFullName())  // Đổi từ getName()
                .username(user.getUsername())  // Thêm mới
                .email(user.getEmail())
                .phone(user.getPhone())
                .birthDate(user.getBirthDate()) // Thêm mới
                .orders(orders)
                .build();
    }
}
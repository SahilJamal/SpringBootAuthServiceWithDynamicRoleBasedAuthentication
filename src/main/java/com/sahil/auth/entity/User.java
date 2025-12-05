package com.sahil.auth.entity;

import com.sahil.auth.utils.AutoAddUUIDUtil;
import com.sahil.auth.utils.AutoUUID;
import jakarta.persistence.*;

import static jakarta.persistence.GenerationType.IDENTITY;
import lombok.*;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDate;

@Entity
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
@EntityListeners({
        AuditingEntityListener.class,
        AutoAddUUIDUtil.class
})
@Table(
        name = "user",
        uniqueConstraints =  {
                @UniqueConstraint(columnNames = {"username","email"}),
                @UniqueConstraint(columnNames = {"email"}),
                @UniqueConstraint(columnNames = {"username"})
        }
)

public class User {
    @Id
    @GeneratedValue(strategy = IDENTITY)
    private Long id;
    @AutoUUID
    private String uuid;
    private String username;
    private String email;
    private String password;
    private String roleId;
    @CreatedDate
    private LocalDate createdDate;
    @LastModifiedDate
    private LocalDate lastModifiedDate;
    @LastModifiedBy
    private String lastModifiedBy;
    @CreatedBy
    private String createdBy;
}

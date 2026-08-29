package com.rest.server.domain.mandalart.entity;

import com.rest.server.domain.user.entity.User;
import com.rest.server.global.entity.BaseEntity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Entity
@Table(name = "mandalart_cell")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class MandalartCell extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "mandalart_cell_id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "grid_index", nullable = false)
    private short gridIndex;

    @Column(name = "cell_index", nullable = false)
    private short cellIndex;

    @Column(name = "content", nullable = false, length = 120)
    private String content;

    private MandalartCell(User user, int gridIndex, int cellIndex, String content) {
        this.user = user;
        this.gridIndex = (short) gridIndex;
        this.cellIndex = (short) cellIndex;
        this.content = content;
    }

    public static MandalartCell create(User user, int gridIndex, int cellIndex, String content) {
        return new MandalartCell(user, gridIndex, cellIndex, content);
    }

    public void updateContent(String content) {
        this.content = content;
    }
}

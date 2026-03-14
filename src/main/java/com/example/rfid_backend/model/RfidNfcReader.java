package com.example.rfid_backend.model;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name="rfid_nfc_readers_logs")
public class RfidNfcReader {
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Integer id;

    @Column(name="device_id", nullable=false)
    private String deviceId;

    @Column(name="module", nullable=false)
    private String module;

    @Column(name="uid", nullable=false)
    private String uid;

    @Column(name="ts")
    private Long ts;

    @Column(name = "received_at", nullable = false, updatable = false)
    private Instant receivedAt;
}

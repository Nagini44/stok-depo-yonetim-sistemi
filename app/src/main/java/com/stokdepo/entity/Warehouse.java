package com.stokdepo.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;

@Entity
@Table(name = "warehouses")
public class Warehouse {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "warehouse_id")
    private Integer warehouseId;

    @NotBlank(message = "Depo adı zorunludur")
    @Column(name = "warehouse_name", nullable = false, unique = true, length = 120)
    private String warehouseName;

    @NotBlank(message = "Adres zorunludur")
    @Column(name = "address", nullable = false, length = 255)
    private String address;

    @Column(name = "phone", length = 30)
    private String phone;

    public Integer getWarehouseId() { return warehouseId; }
    public void setWarehouseId(Integer warehouseId) { this.warehouseId = warehouseId; }

    public String getWarehouseName() { return warehouseName; }
    public void setWarehouseName(String warehouseName) { this.warehouseName = warehouseName; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
}

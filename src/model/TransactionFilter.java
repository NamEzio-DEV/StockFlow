package model;

import java.time.LocalDate;

/** Dieu kien loc phieu; truong null/rong nghia la khong loc. */
public record TransactionFilter(String type, String code, LocalDate from, LocalDate to,
                                Integer warehouseId, Integer supplierId, String creator, String status) {
}

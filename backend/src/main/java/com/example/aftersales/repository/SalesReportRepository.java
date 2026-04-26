package com.example.aftersales.repository;

import com.example.aftersales.entity.SalesReport;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface SalesReportRepository extends JpaRepository<SalesReport, Long> {

    Optional<SalesReport> findByReportDate(LocalDate reportDate);

    List<SalesReport> findByReportDateBetweenOrderByReportDateDesc(LocalDate start, LocalDate end);

    boolean existsByReportDate(LocalDate reportDate);
}

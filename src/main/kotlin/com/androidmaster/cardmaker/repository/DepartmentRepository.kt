package com.androidmaster.cardmaker.repository



import com.androidmaster.cardmaker.model.Department
import org.springframework.data.jpa.repository.JpaRepository

interface DepartmentRepository : JpaRepository<Department, Long>

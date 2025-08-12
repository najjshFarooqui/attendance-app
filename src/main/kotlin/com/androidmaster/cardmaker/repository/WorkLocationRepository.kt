package com.androidmaster.cardmaker.repository

import com.androidmaster.cardmaker.model.AppUser
import com.androidmaster.cardmaker.model.Department
import com.androidmaster.cardmaker.model.WorkLocation
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param




    interface WorkLocationRepository : JpaRepository<WorkLocation, Long>

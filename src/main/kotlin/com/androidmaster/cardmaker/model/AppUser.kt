package com.androidmaster.cardmaker.model
import jakarta.persistence.*

/*@Entity  // ✅ Add this annotation
@Table(name = "app_user")
data class AppUser(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,

    val name: String,

    @Column(unique = true)
    val username: String,

    @Column(unique = true)
    val email: String,

    val password: String,

    val departmentId: Long = 1
)*/


@Entity
@Table(name = "app_user")
data class AppUser(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,

    val name: String,

    @Column(unique = true)
    val username: String,

    @Column(unique = true)
    val email: String,

    val password: String,

    val departmentId: Long = 1,


    @ManyToMany
    @JoinTable(
        name = "user_work_locations",
        joinColumns = [JoinColumn(name = "user_id")],
        inverseJoinColumns = [JoinColumn(name = "work_location_id")]
    )
    val workLocations: MutableSet<WorkLocation> = mutableSetOf()
)







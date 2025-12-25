package aston.lab.notificationsserver.data.model

import aston.lab.notificationsserver.data.model.enums.TemplateName
import aston.lab.notificationsserver.data.model.converter.TemplateNameConverter
import jakarta.persistence.*
import org.hibernate.annotations.UuidGenerator
import java.util.*

@Entity
@Table(name = "template")
data class Template(

    @Id
    @GeneratedValue
    @UuidGenerator
    @Column(name = "id")
    val id: UUID? = null,

    @Convert(converter = TemplateNameConverter::class)
    @Column(name = "template_name", nullable = false, unique = true)
    var templateName: TemplateName,

    @Column(name = "template_description", nullable = false)
    var templateDescription: String,

    @Column(name = "title", nullable = false)
    var title: String,

    @Column(name = "content", nullable = false)
    var content: String,

    @OneToMany(mappedBy = "template")
    var notifications: MutableList<Notification>? = mutableListOf(),
)

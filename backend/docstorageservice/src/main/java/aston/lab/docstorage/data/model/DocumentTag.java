package aston.lab.docstorage.data.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.MapsId;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import lombok.Builder;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "document_tags")
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DocumentTag {

    @EmbeddedId
    private DocumentTagId id;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("documentId")
    @JoinColumn(name = "document_id", nullable = false, foreignKey = @ForeignKey(name = "fk_document_tags_document"))
    private Document document;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("tagId")
    @JoinColumn(name = "tag_id", nullable = false, foreignKey = @ForeignKey(name = "fk_document_tags_tag"))
    private Tag tag;

}

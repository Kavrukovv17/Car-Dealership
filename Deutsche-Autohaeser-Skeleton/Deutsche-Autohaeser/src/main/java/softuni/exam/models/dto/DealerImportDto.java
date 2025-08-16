package softuni.exam.models.dto;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;

import java.util.List;

@XmlRootElement(name = "dealers")
@XmlAccessorType(XmlAccessType.FIELD)
public class DealerImportDto {

    @XmlElement(name = "dealer")
    private List<DealerDto> dealers;

    public List<DealerDto> getDealers() {
        return dealers;
    }

    public void setDealers(List<DealerDto> dealers) {
        this.dealers = dealers;
    }
}

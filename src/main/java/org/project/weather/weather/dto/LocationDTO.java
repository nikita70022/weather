package org.project.weather.weather.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

@Getter @Setter
@AllArgsConstructor
@NoArgsConstructor
public class LocationDTO {
    private long id;
    private String name;
    @JsonProperty("lat")
    private BigDecimal latitude;
    @JsonProperty("lon")
    private BigDecimal longitude;

    public void setLatitude(BigDecimal latitude) {
        this.latitude = latitude.setScale(2, RoundingMode.HALF_UP);
    }

    public void setLongitude(BigDecimal longitude) {
        this.longitude = longitude.setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }

        if (!(o instanceof LocationDTO)) {
            return false;
        }
        LocationDTO locationDTO = (LocationDTO) o;
        return this.name.equalsIgnoreCase(locationDTO.getName())
                && this.latitude.compareTo(locationDTO.getLatitude()) == 0
                && this.longitude.compareTo(locationDTO.getLongitude()) == 0;
    }

    @Override
    public int hashCode() {
        return Objects.hash(latitude.stripTrailingZeros(), longitude.stripTrailingZeros());
    }
}
package stream.happyhobo.tubearchivistmcp.api;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * SponsorBlock segment.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record ApiSponsorBlockSegment(
		@JsonProperty("actionType") String actionType,
		@JsonProperty("videoDuration") Double videoDuration,
		List<Double> segment,
		Long votes,
		String category,
		@JsonProperty("UUID") String uuid,
		Integer locked) {

}

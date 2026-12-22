package stream.happyhobo.tubearchivistmcp.api;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * SponsorBlock data attached to a video.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record ApiSponsorBlock(
		@JsonProperty("is_enabled") Boolean enabled,
		@JsonProperty("last_refresh") Long lastRefresh,
		@JsonProperty("has_unlocked") Boolean hasUnlocked,
		List<ApiSponsorBlockSegment> segments) {

}

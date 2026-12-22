package stream.happyhobo.tubearchivistmcp.api;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * Request and echoed response for POST /api/channel/.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record ApiChannelSubscriptionRequest(List<ApiChannelSubscriptionItem> data) {

}

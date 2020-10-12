/* by jinxin */
package leshan.server.mqtt.impl;

import org.eclipse.leshan.ResponseCode;
import org.eclipse.leshan.core.node.LwM2mNode;
import org.eclipse.leshan.core.response.LwM2mResponse;
import org.eclipse.leshan.util.Validate;

public class ErrorResponse extends LwM2mResponse {

    private final String errmsg;

    public ErrorResponse(ResponseCode code, String errText) {
        super(code);
        if(errText != "") { //errText is from device endpoint
            this.errmsg = errText;
        }
        else {
            switch (code) {
                case BADOPTION:
                    this.errmsg = "error: bad option";
                    break;
                case FORBIDDEN:
                    this.errmsg = "error: forbidden";
                    break;
                case BAD_REQUEST:
                    this.errmsg = "error: bad request";
                    break;
                case SERVER_ERROR:
                    this.errmsg = "error: server error";
                    break;
                case NOT_IMPLEMENTED:
                    this.errmsg = "error: not implemented";
                    break;
                default:
                    this.errmsg = "error: unknown error";
                    break;
            }
        }
    }

    /**
     * Get the {@link LwM2mNode} value returned as response payload.
     *
     * @return the value or <code>null</code> if the client returned an error response.
     */
    public String getErrmsg() {
        return errmsg;
    }

    @Override
    public String toString() {
        return String.format("ValueResponse [errmsg=%s, code=%s]", errmsg, code);
    }
}

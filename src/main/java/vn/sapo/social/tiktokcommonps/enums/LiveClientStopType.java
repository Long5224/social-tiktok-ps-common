package vn.sapo.social.tiktokcommonps.enums;

public enum LiveClientStopType
{
    /**
     * Initiates the websocket close handshake. This method does not block<br> In oder to make sure
     * the connection is closed use {@link LiveClientStopType#CLOSE_BLOCKING}
     */
    NORMAL,
    /**
     * Same as {@link LiveClientStopType#NORMAL} but blocks until the websocket closed or failed to do so.<br>
     *
     * @apiNote Can throw {@link InterruptedException} when/if the threads get interrupted
     */
    CLOSE_BLOCKING,
    /**
     * This will close the connection immediately without a proper close handshake.
     * The code and the message therefore won't be transferred over the wire also they will be forwarded to onClose/onWebsocketClose. */
    DISCONNECT
}

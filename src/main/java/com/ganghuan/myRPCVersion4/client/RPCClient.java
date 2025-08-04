package com.mei.myRPCVersion4.client;


import com.mei.myRPCVersion4.common.RPCRequest;
import com.mei.myRPCVersion4.common.RPCResponse;

public interface RPCClient {
    RPCResponse sendRequest(RPCRequest request);
}

package com.mei.myRPCVersion6.client;


import com.mei.myRPCVersion6.common.RPCRequest;
import com.mei.myRPCVersion6.common.RPCResponse;

public interface RPCClient {
    RPCResponse sendRequest(RPCRequest request);
}

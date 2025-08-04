package com.mei.myRPCVersion7.client;


import com.mei.myRPCVersion7.common.RPCRequest;
import com.mei.myRPCVersion7.common.RPCResponse;

public interface RPCClient {
    RPCResponse sendRequest(RPCRequest request);
}
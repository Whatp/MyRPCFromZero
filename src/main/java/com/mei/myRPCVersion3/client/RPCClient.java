package com.mei.myRPCVersion3.client;


import com.mei.myRPCVersion3.common.RPCRequest;
import com.mei.myRPCVersion3.common.RPCResponse;

public interface RPCClient {
    RPCResponse sendRequest(RPCRequest request);
}

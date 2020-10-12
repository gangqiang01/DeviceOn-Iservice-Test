//
// Source code recreated from a .class file by IntelliJ IDEA
// (powered by Fernflower decompiler)
//

package org.eclipse.leshan.server.request;

import org.eclipse.leshan.core.request.CreateRequest;
import org.eclipse.leshan.core.request.DeleteRequest;
import org.eclipse.leshan.core.request.DiscoverRequest;
import org.eclipse.leshan.core.request.ExecuteRequest;
import org.eclipse.leshan.core.request.ObserveRequest;
import org.eclipse.leshan.core.request.ReadRequest;
import org.eclipse.leshan.core.request.WriteAttributesRequest;
import org.eclipse.leshan.core.request.WriteRequest;

public interface LwM2mRequestVisitor {
    void visit(ReadRequest var1);

    void visit(DiscoverRequest var1);

    void visit(WriteRequest var1);

    void visit(WriteAttributesRequest var1);

    void visit(ExecuteRequest var1);

    void visit(CreateRequest var1);

    void visit(DeleteRequest var1);

    void visit(ObserveRequest var1);
}


package com.merkle.oss.magnolia.powernode.mock;

import static java.util.stream.Collectors.toMap;

import info.magnolia.jcr.RuntimeRepositoryException;
import info.magnolia.jcr.util.NodeUtil;
import info.magnolia.test.mock.jcr.MockWorkspace;

import java.util.Map;
import java.util.stream.StreamSupport;

import javax.jcr.Property;
import javax.jcr.RepositoryException;
import javax.jcr.Value;

import org.apache.commons.lang3.StringUtils;

import com.machinezoo.noexception.Exceptions;

public class MockSession extends info.magnolia.test.mock.jcr.MockSession {
	public MockSession(final String name) {
		super(name);
		setRootNode(new MockNode(this));
	}
	public MockSession(final MockWorkspace workspace) {
		super(workspace);
		setRootNode(new MockNode(this));
	}

	@Override
	public void move(final String srcAbsPath, final String destAbsPath) {
		try {
			final String destParentPath = StringUtils.substringBeforeLast(destAbsPath, "/");
			final String destName = StringUtils.substringAfterLast(destAbsPath, "/");
			final MockNode srcNode = (MockNode) getNode(srcAbsPath);
			final Iterable<Property> props = srcNode::getProperties;
			final Map<String, ? extends Value> propValues = StreamSupport.stream(props.spliterator(), false)
					.collect(toMap(
							Exceptions.wrap().function(Property::getName),
							Exceptions.wrap().function(Property::getValue)));

			final MockNode parent = (MockNode) NodeUtil.createPath(getRootNode(), destParentPath, "mgnl:content");
			final MockNode dest = new MockNode(destName, srcNode.getPrimaryNodeType().getName(), propValues, srcNode.getChildren());
			if (parent.hasNode(dest.getName())) {
				throw new IllegalStateException("Attempted to move node to parent which already has child node with same name");
			}
			parent.addNode(dest);
			getNode(srcAbsPath).remove();
		} catch (RepositoryException e) {
			throw new RuntimeRepositoryException(e);
		}
	}
}

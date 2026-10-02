package com.merkle.oss.magnolia.powernode;

import info.magnolia.jcr.decoration.AbstractContentDecorator;
import info.magnolia.jcr.util.NodeTypes;
import info.magnolia.jcr.util.NodeUtil;
import info.magnolia.jcr.wrapper.I18nNodeWrapper;

import java.util.Objects;

import javax.jcr.Node;
import javax.jcr.NodeIterator;

import jakarta.annotation.Nullable;

public abstract class AbstractPowerNodeDecorator<N extends AbstractPowerNode<N>> extends AbstractContentDecorator {

	protected abstract N wrapNodeInternal(final Node node);
	protected abstract Node unwrapNodeInternal(final Node node);

	@Override
	@Nullable
	public N wrapNode(@Nullable final Node node) {
		if(node == null) {
			return null;
		}
		if(node instanceof AbstractPowerNode) {
			return (N) node;
		}
		return wrapNodeInternal(unwrap(node));
	}

	private Node unwrap(final Node node) {
		if(!isMissingNode(node)) {
			return unwrapPowerNode(unwrapI18n(node));
		}
		return node;
	}
	private Node unwrapPowerNode(final Node node) {
        if(isDecorating(node)) {
			return unwrapNodeInternal(node);
		}
		return node;
	}
    protected Node unwrapI18n(final Node node) {
        if (NodeUtil.isWrappedWith(node, I18nNodeWrapper.class)) {
            return NodeUtil.deepUnwrapAll(node, I18nNodeWrapper.class);
        }
        return node;
    }

	//info.magnolia.ui.editor.converter.MissingNode
	boolean isMissingNode(final Node node) {
		try {
			return Objects.equals(node.getIdentifier(), node.getPath()) && node.isNodeType(NodeTypes.Deleted.NAME);
		} catch (Exception e) {
			return false;
		}
	}

	@Override
	public PowerNodeIterator<N> wrapNodeIterator(final NodeIterator nodeIterator) {
		return new PowerNodeIterator<>(this, nodeIterator);
	}

	@Override
	public boolean isMultipleWrapEnabled() {
		return false;
	}
}

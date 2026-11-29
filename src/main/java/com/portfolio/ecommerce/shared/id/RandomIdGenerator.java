package com.portfolio.ecommerce.shared.id;

import org.hibernate.engine.spi.SharedSessionContractImplementor;
import org.hibernate.generator.BeforeExecutionGenerator;
import org.hibernate.generator.EventType;
import org.hibernate.generator.EventTypeSets;
import org.hibernate.generator.GeneratorCreationContext;

import java.lang.reflect.Member;
import java.util.EnumSet;

public class RandomIdGenerator implements BeforeExecutionGenerator {

	private final int length;
	private final int groupSize;

	public RandomIdGenerator(RandomId config, Member member, GeneratorCreationContext context) {
		this.length = config.length();
		this.groupSize = config.groupSize();
	}

	@Override
	public Object generate(SharedSessionContractImplementor session, Object owner, Object currentValue, EventType eventType) {
		if (currentValue != null) {
			return currentValue;
		}
		return groupSize > 0 ? RandomIds.generate(length, groupSize) : RandomIds.generate(length);
	}

	@Override
	public EnumSet<EventType> getEventTypes() {
		return EventTypeSets.INSERT_ONLY;
	}

}

package com.portfolio.ecommerce.item;

import com.portfolio.ecommerce.item.dto.ItemRequest;
import com.portfolio.ecommerce.shared.exception.NotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ItemService {

	private final ItemRepository itemRepository;

	public ItemService(ItemRepository itemRepository) {
		this.itemRepository = itemRepository;
	}

	@Transactional
	public Item create(ItemRequest request) {
		return itemRepository.save(new Item(request.name().trim(), request.stock(), request.price()));
	}

	@Transactional
	public Item update(String id, ItemRequest request) {
		Item item = findById(id);
		item.update(request.name().trim(), request.stock(), request.price());
		return item;
	}

	@Transactional(readOnly = true)
	public Item findById(String id) {
		return itemRepository.findById(id).orElseThrow(() -> new NotFoundException("Item", id));
	}

	@Transactional(readOnly = true)
	public List<Item> findAll() {
		return itemRepository.findAll();
	}

}

package com.portfolio.ecommerce.item;

import com.portfolio.ecommerce.item.dto.ItemRequest;
import com.portfolio.ecommerce.item.dto.ItemResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/items")
public class ItemController {

	private final ItemService itemService;

	public ItemController(ItemService itemService) {
		this.itemService = itemService;
	}

	@PostMapping
	public ResponseEntity<ItemResponse> create(@Valid @RequestBody ItemRequest request) {
		ItemResponse response = ItemResponse.from(itemService.create(request));
		URI location = ServletUriComponentsBuilder.fromCurrentRequest()
				.path("/{id}").buildAndExpand(response.id()).toUri();
		return ResponseEntity.created(location).body(response);
	}

	@PutMapping("/{id}")
	public ItemResponse update(@PathVariable String id, @Valid @RequestBody ItemRequest request) {
		return ItemResponse.from(itemService.update(id, request));
	}

	@GetMapping("/{id}")
	public ItemResponse findById(@PathVariable String id) {
		return ItemResponse.from(itemService.findById(id));
	}

	@GetMapping
	public List<ItemResponse> findAll() {
		return itemService.findAll().stream().map(ItemResponse::from).toList();
	}

}

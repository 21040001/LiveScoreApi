package com.APi.LiveScore.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.APi.LiveScore.dto.FixturesListByDate;
import com.APi.LiveScore.service.controllerService.FixtureService;

@RestController
@RequestMapping("/fixtures")
public class FixtureController {

	@Autowired
	private FixtureService service;
	
	@RequestMapping(value = "/dashbord", method = {RequestMethod.POST, RequestMethod.HEAD})
	public void dashbord() {
	    System.out.print("live dashbord chaqirdi");
	}
	
	@GetMapping("")
	public List<FixturesListByDate> getFixtureByDate(@RequestParam String date, @RequestParam String timezone){
		return service.getFixturesByDate(date, timezone);
	}
}

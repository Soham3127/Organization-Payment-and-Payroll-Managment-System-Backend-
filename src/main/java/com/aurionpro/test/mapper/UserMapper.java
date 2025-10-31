package com.aurionpro.test.mapper;

import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

import com.aurionpro.test.dto.LoginResponse;
import com.aurionpro.test.dto.RegisterOrganizationResponse;
import com.aurionpro.test.entity.Organization;
import com.aurionpro.test.entity.User;
@Component
public class UserMapper {
private final ModelMapper modelMapper;

public UserMapper(ModelMapper modelMapper) {
	super();
	this.modelMapper = modelMapper;
}
public RegisterOrganizationResponse toRegisterOrgResponse(Organization org) {
	RegisterOrganizationResponse dto=modelMapper.map(org, RegisterOrganizationResponse.class);
	dto.setEmail(org.getUser().getEmail());
	return dto;
}
public LoginResponse toLoginResponse(User user,String token,Long orgId) {
	return LoginResponse.builder()
			.token(token)
			.role(user.getRoles().iterator().next().getRoleName())
			.orgId(orgId)
			.build();
}
}

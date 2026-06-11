import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { UserService } from '../services/user.service';

@Component({
  selector: 'app-users',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './users.html',
  styleUrls: ['./users.css']
})
export class UsersComponent {

  users: any[] = [];

  constructor(private userService: UserService) {}

  ngOnInit() {
    this.loadUsers();
  }

    loadUsers() {
    this.userService.getAllUsers().subscribe(data => {
      console.log("Users from backend:", data); // DEBUG
      this.users = data;
    });
  }

  // approve(id: number) {
  //   this.userService.approveUser(id).subscribe(() => {
  //     this.loadUsers();
  //   });
  // }
//   reject(id: number) {
//   // your reject logic here
//   console.log('Rejected user id:', id);
// }
}